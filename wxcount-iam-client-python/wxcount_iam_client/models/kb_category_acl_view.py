  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class KbCategoryAclView(BaseModel):
     # noqa: E501
    effective_owner_team_id: Optional[StrictStr] = Field(default=None, alias="effectiveOwnerTeamId")
    id: StrictInt
    owner_team_id: Optional[StrictStr] = Field(default=None, alias="ownerTeamId")
    owner_user_id: Optional[StrictStr] = Field(default=None, alias="ownerUserId")
    path: Annotated[str, Field(min_length=1, strict=True)]
    __properties: ClassVar[List[str]] = ["effectiveOwnerTeamId", "id", "ownerTeamId", "ownerUserId", "path"]

    @field_validator('path')
    def path_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[0-9]+(\.[0-9]+)*", value):
            raise ValueError(r"must validate the regular expression /[0-9]+(\.[0-9]+)*/")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "effectiveOwnerTeamId": obj.get("effectiveOwnerTeamId"),
            "id": obj.get("id"),
            "ownerTeamId": obj.get("ownerTeamId"),
            "ownerUserId": obj.get("ownerUserId"),
            "path": obj.get("path")
        })
        return _obj
