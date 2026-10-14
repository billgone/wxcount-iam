  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictStr
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class AclInvalidateInstanceChainRequest(BaseModel):
     # noqa: E501
    new_ancestor_ids: Optional[List[StrictStr]] = Field(default=None, alias="newAncestorIds")
    old_ancestor_ids: Optional[List[StrictStr]] = Field(default=None, alias="oldAncestorIds")
    resource_type: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="resourceType")
    tenant_code: Annotated[str, Field(min_length=1, strict=True)] = Field(alias="tenantCode")
    __properties: ClassVar[List[str]] = ["newAncestorIds", "oldAncestorIds", "resourceType", "tenantCode"]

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
            "newAncestorIds": obj.get("newAncestorIds"),
            "oldAncestorIds": obj.get("oldAncestorIds"),
            "resourceType": obj.get("resourceType"),
            "tenantCode": obj.get("tenantCode")
        })
        return _obj
