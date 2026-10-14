  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictBool, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class RoleCreateRequest(BaseModel):
     # noqa: E501
    code: Annotated[str, Field(min_length=0, strict=True, max_length=64)]
    description: Optional[Annotated[str, Field(min_length=0, strict=True, max_length=2000)]] = None
    is_super: Optional[StrictBool] = Field(default=None, alias="isSuper")
    name: Annotated[str, Field(min_length=0, strict=True, max_length=255)]
    owner_team_id: Annotated[str, Field(strict=True)] = Field(alias="ownerTeamId")
    permission_codes: Optional[List[Annotated[str, Field(strict=True)]]] = Field(default=None, alias="permissionCodes")
    __properties: ClassVar[List[str]] = ["code", "description", "isSuper", "name", "ownerTeamId", "permissionCodes"]

    @field_validator('owner_team_id')
    def owner_team_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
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
            "code": obj.get("code"),
            "description": obj.get("description"),
            "isSuper": obj.get("isSuper"),
            "name": obj.get("name"),
            "ownerTeamId": obj.get("ownerTeamId"),
            "permissionCodes": obj.get("permissionCodes")
        })
        return _obj
